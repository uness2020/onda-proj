import React, { useState, useEffect, useMemo } from 'react';
import { Table, Form, Row, Col, Button, Pagination, InputGroup, Badge, Spinner } from 'react-bootstrap';
import { toast } from 'react-toastify';

const EnhancedTable = ({
  data = [],
  columns = [],
  loading = false,
  totalElements = 0,
  currentPage = 0,
  pageSize = 10,
  onPageChange,
  onPageSizeChange,
  onSort,
  onSearch,
  onFilter,
  searchable = true,
  filterable = true,
  sortable = true,
  pageSizeOptions = [5, 10, 25, 50, 100],
  emptyMessage = "No data available",
  className = "",
  striped = true,
  hover = true,
  responsive = true
}) => {
  const [searchTerm, setSearchTerm] = useState('');
  const [sortField, setSortField] = useState('');
  const [sortDirection, setSortDirection] = useState('asc');
  const [filters, setFilters] = useState({});

  // Calculate pagination info
  const totalPages = Math.ceil(totalElements / pageSize);
  const startItem = currentPage * pageSize + 1;
  const endItem = Math.min((currentPage + 1) * pageSize, totalElements);

  // Handle search with debouncing
  useEffect(() => {
    const timeoutId = setTimeout(() => {
      if (onSearch) {
        onSearch(searchTerm);
      }
    }, 500);

    return () => clearTimeout(timeoutId);
  }, [searchTerm, onSearch]);

  // Handle sorting
  const handleSort = (field) => {
    if (!sortable || !onSort) return;

    let newDirection = 'asc';
    if (sortField === field && sortDirection === 'asc') {
      newDirection = 'desc';
    }

    setSortField(field);
    setSortDirection(newDirection);
    onSort(field, newDirection);
  };

  // Handle filter change
  const handleFilterChange = (field, value) => {
    const newFilters = { ...filters, [field]: value };
    if (!value) {
      delete newFilters[field];
    }
    setFilters(newFilters);
    if (onFilter) {
      onFilter(newFilters);
    }
  };

  // Generate pagination items
  const generatePaginationItems = () => {
    const items = [];
    const maxVisiblePages = 5;
    
    // First page
    if (currentPage > 2) {
      items.push(
        <Pagination.Item key={0} onClick={() => onPageChange(0)}>
          1
        </Pagination.Item>
      );
      if (currentPage > 3) {
        items.push(<Pagination.Ellipsis key="start-ellipsis" />);
      }
    }

    // Pages around current page
    const startPage = Math.max(0, currentPage - 2);
    const endPage = Math.min(totalPages - 1, currentPage + 2);

    for (let page = startPage; page <= endPage; page++) {
      items.push(
        <Pagination.Item
          key={page}
          active={page === currentPage}
          onClick={() => onPageChange(page)}
        >
          {page + 1}
        </Pagination.Item>
      );
    }

    // Last page
    if (currentPage < totalPages - 3) {
      if (currentPage < totalPages - 4) {
        items.push(<Pagination.Ellipsis key="end-ellipsis" />);
      }
      items.push(
        <Pagination.Item key={totalPages - 1} onClick={() => onPageChange(totalPages - 1)}>
          {totalPages}
        </Pagination.Item>
      );
    }

    return items;
  };

  // Render sort icon
  const renderSortIcon = (field) => {
    if (!sortable || sortField !== field) {
      return <span className="text-muted ms-1">↕️</span>;
    }
    return (
      <span className="ms-1">
        {sortDirection === 'asc' ? '↑' : '↓'}
      </span>
    );
  };

  // Render filter input for column
  const renderColumnFilter = (column) => {
    if (!filterable || !column.filterable) return null;

    const filterValue = filters[column.key] || '';

    if (column.filterType === 'select' && column.filterOptions) {
      return (
        <Form.Select
          size="sm"
          value={filterValue}
          onChange={(e) => handleFilterChange(column.key, e.target.value)}
          className="mt-1"
        >
          <option value="">All</option>
          {column.filterOptions.map(option => (
            <option key={option.value} value={option.value}>
              {option.label}
            </option>
          ))}
        </Form.Select>
      );
    }

    return (
      <Form.Control
        size="sm"
        type="text"
        placeholder={`Filter ${column.header}`}
        value={filterValue}
        onChange={(e) => handleFilterChange(column.key, e.target.value)}
        className="mt-1"
      />
    );
  };

  // Render cell content
  const renderCellContent = (item, column) => {
    if (column.render) {
      return column.render(item[column.key], item);
    }
    
    const value = item[column.key];
    
    if (column.type === 'badge') {
      const badgeVariant = column.getBadgeVariant ? column.getBadgeVariant(value) : 'secondary';
      return <Badge bg={badgeVariant}>{value}</Badge>;
    }
    
    if (column.type === 'date') {
      return value ? new Date(value).toLocaleDateString() : '-';
    }
    
    if (column.type === 'datetime') {
      return value ? new Date(value).toLocaleString() : '-';
    }
    
    if (column.type === 'currency') {
      return value ? `$${parseFloat(value).toFixed(2)}` : '-';
    }
    
    return value || '-';
  };

  return (
    <div className={`enhanced-table ${className}`}>
      {/* Search and Controls */}
      {(searchable || filterable) && (
        <Row className="mb-3">
          {searchable && (
            <Col md={6}>
              <InputGroup>
                <InputGroup.Text>🔍</InputGroup.Text>
                <Form.Control
                  type="text"
                  placeholder="Search..."
                  value={searchTerm}
                  onChange={(e) => setSearchTerm(e.target.value)}
                />
              </InputGroup>
            </Col>
          )}
          <Col md={6} className="d-flex justify-content-end align-items-center">
            <Form.Select
              size="sm"
              value={pageSize}
              onChange={(e) => onPageSizeChange && onPageSizeChange(parseInt(e.target.value))}
              style={{ width: 'auto' }}
              className="me-2"
            >
              {pageSizeOptions.map(size => (
                <option key={size} value={size}>{size} per page</option>
              ))}
            </Form.Select>
            <small className="text-muted">
              Showing {totalElements > 0 ? startItem : 0} to {endItem} of {totalElements} entries
            </small>
          </Col>
        </Row>
      )}

      {/* Table */}
      <div className={responsive ? 'table-responsive' : ''}>
        <Table striped={striped} hover={hover} className="mb-0">
          <thead className="table-dark">
            <tr>
              {columns.map((column) => (
                <th
                  key={column.key}
                  className={sortable && column.sortable !== false ? 'sortable-header' : ''}
                  onClick={() => column.sortable !== false && handleSort(column.key)}
                  style={{ cursor: sortable && column.sortable !== false ? 'pointer' : 'default' }}
                >
                  <div>
                    {column.header}
                    {sortable && column.sortable !== false && renderSortIcon(column.key)}
                  </div>
                  {renderColumnFilter(column)}
                </th>
              ))}
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <tr>
                <td colSpan={columns.length} className="text-center py-4">
                  <Spinner animation="border" role="status">
                    <span className="visually-hidden">Loading...</span>
                  </Spinner>
                  <div className="mt-2">Loading...</div>
                </td>
              </tr>
            ) : data.length === 0 ? (
              <tr>
                <td colSpan={columns.length} className="text-center py-4 text-muted">
                  {emptyMessage}
                </td>
              </tr>
            ) : (
              data.map((item, index) => (
                <tr key={item.id || index}>
                  {columns.map((column) => (
                    <td key={column.key} className={column.className || ''}>
                      {renderCellContent(item, column)}
                    </td>
                  ))}
                </tr>
              ))
            )}
          </tbody>
        </Table>
      </div>

      {/* Pagination */}
      {totalPages > 1 && (
        <Row className="mt-3">
          <Col className="d-flex justify-content-center">
            <Pagination>
              <Pagination.First
                disabled={currentPage === 0}
                onClick={() => onPageChange(0)}
              />
              <Pagination.Prev
                disabled={currentPage === 0}
                onClick={() => onPageChange(currentPage - 1)}
              />
              
              {generatePaginationItems()}
              
              <Pagination.Next
                disabled={currentPage === totalPages - 1}
                onClick={() => onPageChange(currentPage + 1)}
              />
              <Pagination.Last
                disabled={currentPage === totalPages - 1}
                onClick={() => onPageChange(totalPages - 1)}
              />
            </Pagination>
          </Col>
        </Row>
      )}
    </div>
  );
};

export default EnhancedTable;
